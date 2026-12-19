package dev.windhauk.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.windhauk.R
import dev.windhauk.ui.glass.GlassSurface

object Art {
    val hero = 34.sp
    val heading = 22.sp
    val bodyText = 15.sp
    val captionText = 12.sp
    val microText = 10.sp
}

@Composable
fun BrandHeader(onMenu: () -> Unit, brand: String = "WINDHAUK") {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.ic_win_mark),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(9.dp))
            Text(
                brand,
                color = Ink.copy(alpha = 0.40f),
                fontSize = Art.microText,
                letterSpacing = 3.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Box(
            modifier = Modifier
                .height(32.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Ink.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                .clickable(onClick = onMenu)
                .padding(horizontal = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Menu", color = Ink.copy(alpha = 0.72f), fontSize = Art.microText, letterSpacing = 0.5.sp)
        }
    }
}

@Composable
fun HeroTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, color = Ink, fontSize = Art.hero, fontWeight = FontWeight.Light, modifier = modifier)
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        color = Ink.copy(alpha = 0.36f),
        fontSize = Art.microText,
        letterSpacing = 3.sp,
        fontWeight = FontWeight.Medium
    )
}

@Composable
fun PrimaryAction(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(if (enabled) Ink else Ink.copy(alpha = 0.12f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (enabled) Color.Black else Ink.copy(alpha = 0.38f),
            fontSize = Art.bodyText,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun QuickTile(title: String, detail: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    GlassSurface(
        modifier
            .height(92.dp)
            .clickable(onClick = onClick),
        RoundedCornerShape(26.dp)
    ) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.Center) {
            Text(title, color = Ink.copy(alpha = 0.95f), fontSize = Art.bodyText, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(3.dp))
            Text(detail, color = Ink.copy(alpha = 0.38f), fontSize = Art.captionText)
        }
    }
}

@Composable
fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    GlassSurface(modifier.height(96.dp), RoundedCornerShape(26.dp)) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text(value, color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Light)
            Text(label, color = Ink.copy(alpha = 0.38f), fontSize = Art.captionText)
        }
    }
}

@Composable
fun Chip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) Ink else Ink.copy(alpha = 0.06f))
            .border(1.dp, if (selected) Color.Transparent else Ink.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) Color.Black else Ink.copy(alpha = 0.88f),
            fontSize = Art.captionText,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(Ink.copy(alpha = 0.08f)))
}

@Composable
fun EmptyNote(text: String) {
    Text(
        text,
        color = Ink.copy(alpha = 0.40f),
        fontSize = Art.captionText,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}
