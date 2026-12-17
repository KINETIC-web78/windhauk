package dev.windhauk.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Matiere vitree v0 : teinte, bord lumineux et decoupe.
 * La refraction par shader AGSL remplace cette version en phase 1.2.
 */
fun Modifier.glassSurface(
    shape: Shape = RoundedCornerShape(24.dp),
    tint: Color = Color.White.copy(alpha = 0.06f)
): Modifier = this
    .clip(shape)
    .background(tint)
    .border(
        width = 1.dp,
        brush = Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.45f),
                Color.White.copy(alpha = 0.05f),
                Color.White.copy(alpha = 0.20f)
            )
        ),
        shape = shape
    )
