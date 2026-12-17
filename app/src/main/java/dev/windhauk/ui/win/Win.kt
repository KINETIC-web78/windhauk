package dev.windhauk.ui.win

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WinExpression { Neutral, Happy, Focused, Surprised }

@Composable
fun WinSphere(
    diameter: Dp = 160.dp,
    expression: WinExpression = WinExpression.Neutral,
    animate: Boolean = true,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "win")
    val pulse by transition.animateFloat(
        initialValue = 0.965f,
        targetValue = 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val scale = if (animate) pulse else 1f

    Canvas(modifier.size(diameter)) {
        val r = this.size.minDimension / 2f * scale
        val c = Offset(this.size.width / 2f, this.size.height / 2f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x334FA8FF), Color(0x00000000)),
                center = c,
                radius = r * 1.8f
            ),
            radius = r * 1.8f,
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
            color = Color.White.copy(alpha = 0.28f),
            radius = r - 0.75.dp.toPx(),
            center = c,
            style = Stroke(width = 1.5.dp.toPx())
        )

        val eyeRadius = when (expression) {
            WinExpression.Surprised -> r * 0.085f
            else -> r * 0.070f
        }
        val eyeY = when (expression) {
            WinExpression.Happy -> r * -0.02f
            WinExpression.Focused -> r * -0.02f
            else -> r * -0.06f
        }

        if (expression == WinExpression.Happy) {
            drawArc(
                color = Color(0xFF05060A),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.34f, c.y - r * 0.10f),
                size = Size(r * 0.16f, r * 0.14f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = Color(0xFF05060A),
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(c.x + r * 0.18f, c.y - r * 0.10f),
                size = Size(r * 0.16f, r * 0.14f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        } else {
            drawCircle(Color(0xFF05060A), eyeRadius, Offset(c.x - r * 0.27f, c.y + eyeY))
            drawCircle(Color(0xFF05060A), eyeRadius, Offset(c.x + r * 0.27f, c.y + eyeY))
        }

        when (expression) {
            WinExpression.Happy -> drawArc(
                color = Color(0xFF05060A),
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.22f, c.y + r * 0.10f),
                size = Size(r * 0.44f, r * 0.30f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
            WinExpression.Surprised -> drawCircle(
                color = Color(0xFF05060A),
                radius = r * 0.05f,
                center = Offset(c.x, c.y + r * 0.24f)
            )
            WinExpression.Focused -> drawLine(
                color = Color(0xFF05060A),
                start = Offset(c.x - r * 0.16f, c.y + r * 0.26f),
                end = Offset(c.x + r * 0.16f, c.y + r * 0.26f),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            WinExpression.Neutral -> drawArc(
                color = Color(0xFF05060A),
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(c.x - r * 0.20f, c.y + r * 0.08f),
                size = Size(r * 0.40f, r * 0.34f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}
