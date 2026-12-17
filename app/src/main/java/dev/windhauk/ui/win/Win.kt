package dev.windhauk.ui.win

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun WinSphere(diameter: Dp = 160.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(diameter)) {
        val r = this.size.minDimension / 2f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x334FA8FF), Color(0x00000000)),
                center = c,
                radius = r * 1.7f
            ),
            radius = r * 1.7f,
            center = c
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFEAF2FF),
                    Color(0xFF7FB0FF),
                    Color(0xFF1E48C8),
                    Color(0xFF050C20)
                ),
                center = Offset(c.x - r * 0.32f, c.y - r * 0.38f),
                radius = r * 1.5f
            ),
            radius = r,
            center = c
        )

        drawCircle(
            color = Color.White.copy(alpha = 0.30f),
            radius = r - 0.75.dp.toPx(),
            center = c,
            style = Stroke(width = 1.5.dp.toPx())
        )

        val eye = r * 0.070f
        drawCircle(Color(0xFF05060A), eye, Offset(c.x - r * 0.27f, c.y - r * 0.06f))
        drawCircle(Color(0xFF05060A), eye, Offset(c.x + r * 0.27f, c.y - r * 0.06f))

        drawArc(
            color = Color(0xFF05060A),
            startAngle = 25f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(c.x - r * 0.20f, c.y + r * 0.06f),
            size = Size(r * 0.40f, r * 0.36f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
