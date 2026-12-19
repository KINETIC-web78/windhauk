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

/**
 * Echelle typographique de l'interface.
 * Grande pour les titres, jamais en dessous de 12 sp, et tous les boutons
 * ont une cible tactile d'au moins 48 dp.
 */
object Art {
    val hero = 42.sp
    val screen = 36.sp
    val heading = 22.sp
    val bodyText = 17.sp
    val labelText = 15.sp
    val captionText = 14.sp
    val microText = 12.sp
}

/** Bouton Menu commune a tous les ecrans : pilule de verre, 48 dp de haut, libelle 15 sp. */
@Composable
fun MenuPill(onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(shape)
            .border(1.dp, Ink.copy(alpha = 0.20f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "Menu",
            color = Ink.copy(alpha = 0.92f),
            fontSize = Art.labelText,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.2.sp
        )
    }
}

/** En-tete des ecrans secondaires : grand titre a gauche, Menu lisible a droite. */
@Composable
fun ScreenHeader(
    title: String,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title,
                color = Ink,
                fontSize = Art.screen,
                lineHeight = 42.sp,
                letterSpacing = (-0.8).sp,
                fontWeight = FontWeight.Medium
            )
            if (subtitle != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    subtitle,
                    color = Ink.copy(alpha = 0.56f),
                    fontSize = Art.captionText
                )
            }
        }
        Spacer(Modifier.width(Space.m))
        MenuPill(onMenu)
    }
}

/** Barre de marque de l'accueil : le W, le nom, et le Menu. */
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
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                brand,
                color = Ink.copy(alpha = 0.52f),
                fontSize = Art.microText,
                letterSpacing = 3.2.sp,
                fontWeight = FontWeight.Medium
            )
        }
        MenuPill(onMenu)
    }
}

@Composable
fun HeroTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = Ink,
        fontSize = Art.hero,
        lineHeight = 48.sp,
        letterSpacing = (-1.2).sp,
        fontWeight = FontWeight.Medium,
        modifier = modifier
    )
}

/** Grand titre de section, sous le titre d'ecran. */
@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = Ink,
        fontSize = Art.heading,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.2).sp,
        modifier = modifier
    )
}

/** Libelle place au-dessus d'un champ ou d'un reglage. */
@Composable
fun FieldLabel(text: String) {
    Text(
        text,
        color = Ink.copy(alpha = 0.80f),
        fontSize = Art.labelText,
        fontWeight = FontWeight.Medium
    )
}

@Composable
fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        color = Ink.copy(alpha = 0.46f),
        fontSize = Art.microText,
        letterSpacing = 2.4.sp,
        fontWeight = FontWeight.Medium
    )
}

/** Action principale : une seule pilule blanche par ecran, 60 dp de haut. */
@Composable
fun PrimaryAction(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(if (enabled) Ink else Ink.copy(alpha = 0.14f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (enabled) Color.Black else Ink.copy(alpha = 0.44f),
            fontSize = Art.bodyText,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/** Action secondaire en texte : cible tactile 48 dp, sans cadre. */
@Composable
fun TextAction(
    label: String,
    muted: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = Ink.copy(alpha = if (muted) 0.56f else 0.86f),
            fontSize = Art.labelText,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun QuickTile(title: String, detail: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    GlassSurface(
        modifier
            .height(104.dp)
            .clickable(onClick = onClick),
        RoundedCornerShape(28.dp)
    ) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.Center) {
            Text(title, color = Ink.copy(alpha = 0.96f), fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(detail, color = Ink.copy(alpha = 0.48f), fontSize = Art.captionText)
        }
    }
}

@Composable
fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    GlassSurface(modifier.height(110.dp), RoundedCornerShape(28.dp)) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text(value, color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(2.dp))
            Text(label, color = Ink.copy(alpha = 0.48f), fontSize = Art.captionText)
        }
    }
}

/** Puce de choix : 48 dp de haut, libelle 15 sp. */
@Composable
fun Chip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(if (selected) Ink else Ink.copy(alpha = 0.07f))
            .border(1.dp, if (selected) Color.Transparent else Ink.copy(alpha = 0.16f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) Color.Black else Ink.copy(alpha = 0.90f),
            fontSize = Art.labelText,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(Ink.copy(alpha = 0.10f)))
}

@Composable
fun EmptyNote(text: String) {
    Text(
        text,
        color = Ink.copy(alpha = 0.50f),
        fontSize = Art.captionText,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}
