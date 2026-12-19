package dev.windhauk.ui.win

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class WinExpression { Neutral, Happy, Amused, Focused, Surprised, Sleepy, Sad, Annoyed }

private val Core = Color(0xFF04060A)
private val CoreHigh = Color(0xFF2A323D)
private val GlassRim = Color(0xFFF4F8FF)
private val Iceblue = Color(0xFF4FA8FF)
private val FaceInk = Color(0xFFF6F9FF)

@Composable
fun WinCharacter(
    height: Dp = 200.dp,
    expression: WinExpression = WinExpression.Neutral,
    animate: Boolean = true,
    modifier: Modifier = Modifier
) {
    val press = remember { Animatable(1f) }
    val lid = remember { Animatable(1f) }
    var look by remember { mutableStateOf(Offset.Zero) }
    var amused by remember { mutableStateOf(false) }

    val clock = rememberInfiniteTransition(label = "win")
    val breath by clock.animateFloat(
        initialValue = 0.975f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath"
    )
    val drift by clock.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "drift"
    )
    val tilt by clock.animateFloat(
        initialValue = -15f,
        targetValue = -9f,
        animationSpec = infiniteRepeatable(tween(7200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )

    LaunchedEffect(animate) {
        if (!animate) return@LaunchedEffect
        while (true) {
            delay(Random.nextLong(2400L, 6200L))
            lid.animateTo(0.06f, tween(90))
            lid.animateTo(1f, tween(170, easing = FastOutSlowInEasing))
        }
    }

    LaunchedEffect(amused) {
        if (amused) {
            delay(1400)
            amused = false
        }
    }

    val shown = if (amused) WinExpression.Amused else expression
    val breathValue = if (animate) breath else 1f
    val driftValue = if (animate) drift else 0f
    val tiltValue = if (animate) tilt else -14f

    Canvas(
        modifier
            .size(width = height * 0.94f, height = height)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = { offset ->
                        look = Offset(
                            ((offset.x - size.width / 2f) / (size.width / 2f)).coerceIn(-1f, 1f),
                            ((offset.y - size.height / 2f) / (size.height / 2f)).coerceIn(-1f, 1f)
                        )
                        press.animateTo(
                            targetValue = 0.945f,
                            animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)
                        )
                        tryAwaitRelease()
                        press.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = 0.28f, stiffness = Spring.StiffnessLow)
                        )
                        look = Offset.Zero
                    },
                    onDoubleTap = { amused = true }
                )
            }
    ) {
        val u = size.minDimension / 100f
        val cx = size.width / 2f
        val cy = size.height / 2f
        val squash = press.value

        val headR = 25f * u * breathValue
        val headCy = cy - 12f * u + driftValue * 1.3f * u
        val bodyCy = cy + 26.5f * u + driftValue * 0.9f * u
        val eyeY = headCy - 1.5f * u
        val eyeDx = 9.4f * u
        val eyeSize = 6.4f * u
        val eyeLid = if (shown == WinExpression.Sleepy) 0.22f else lid.value

        withTransform({ scale(scaleX = squash, scaleY = squash, pivot = Offset(cx, cy)) }) {

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x22FFFFFF), Color(0x00000000)),
                    center = Offset(cx, cy + 41f * u),
                    radius = 30f * u
                ),
                topLeft = Offset(cx - 30f * u, cy + 44f * u),
                size = Size(60f * u, 12f * u)
            )

            rotate(degrees = tiltValue, pivot = Offset(cx, cy + 2f * u)) {
                drawArc(
                    color = GlassRim.copy(alpha = 0.20f),
                    startAngle = 178f,
                    sweepAngle = 196f,
                    useCenter = false,
                    topLeft = Offset(cx - 26f * u, cy + 24f * u),
                    size = Size(52f * u, 17f * u),
                    style = Stroke(width = 1.7f * u, cap = StrokeCap.Round)
                )
            }

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1B212B), Core),
                    startY = bodyCy - 19.75f * u,
                    endY = bodyCy + 19.75f * u
                ),
                topLeft = Offset(cx - 10f * u, bodyCy - 19.75f * u),
                size = Size(20f * u, 39.5f * u),
                cornerRadius = CornerRadius(10f * u)
            )
            drawRoundRect(
                color = GlassRim.copy(alpha = 0.42f),
                topLeft = Offset(cx - 10f * u, bodyCy - 19.75f * u),
                size = Size(20f * u, 39.5f * u),
                cornerRadius = CornerRadius(10f * u),
                style = Stroke(width = 0.9f * u)
            )

            listOf(-1f, 1f).forEach { side ->
                val lobeCx = cx + side * (headR + 1f * u)
                val lobeCy = headCy + 5.5f * u
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(CoreHigh, Core),
                        center = Offset(lobeCx - 1.4f * u, lobeCy - 2.4f * u),
                        radius = 7f * u
                    ),
                    topLeft = Offset(lobeCx - 3.6f * u, lobeCy - 5.4f * u),
                    size = Size(7.2f * u, 10.8f * u)
                )
                drawOval(
                    color = GlassRim.copy(alpha = 0.35f),
                    topLeft = Offset(lobeCx - 3.6f * u, lobeCy - 5.4f * u),
                    size = Size(7.2f * u, 10.8f * u),
                    style = Stroke(width = 0.8f * u)
                )
            }

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(CoreHigh, Color(0xFF0A0E14), Core),
                    center = Offset(cx - headR * 0.34f, headCy - headR * 0.42f),
                    radius = headR * 1.45f
                ),
                topLeft = Offset(cx - headR, headCy - headR * 0.94f),
                size = Size(headR * 2f, headR * 1.88f)
            )

            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(Iceblue.copy(alpha = 0.16f), Color(0x00000000)),
                    center = Offset(cx + headR * 0.30f, headCy + headR * 0.52f),
                    radius = headR * 1.1f
                ),
                topLeft = Offset(cx - headR, headCy - headR * 0.94f),
                size = Size(headR * 2f, headR * 1.88f)
            )

            drawOval(
                color = GlassRim.copy(alpha = 0.30f),
                topLeft = Offset(cx - headR, headCy - headR * 0.94f),
                size = Size(headR * 2f, headR * 1.88f),
                style = Stroke(width = 1.5f * u)
            )
            drawArc(
                color = GlassRim.copy(alpha = 0.92f),
                startAngle = 168f,
                sweepAngle = 96f,
                useCenter = false,
                topLeft = Offset(cx - headR, headCy - headR * 0.94f),
                size = Size(headR * 2f, headR * 1.88f),
                style = Stroke(width = 1.9f * u, cap = StrokeCap.Round)
            )
            drawArc(
                color = GlassRim.copy(alpha = 0.45f),
                startAngle = 38f,
                sweepAngle = 42f,
                useCenter = false,
                topLeft = Offset(cx - headR * 0.9f, headCy + headR * 0.28f),
                size = Size(headR * 1.8f, headR * 1.2f),
                style = Stroke(width = 1.6f * u, cap = StrokeCap.Round)
            )

            val gazeX = look.x * 1.9f * u
            val gazeY = look.y * 1.4f * u

            listOf(-1f, 1f).forEach { side ->
                val ex = cx + side * eyeDx
                val ey = eyeY + gazeY
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(FaceInk, Color(0xFFC9D8EE)),
                        center = Offset(ex - eyeSize * 0.18f, ey - eyeSize * 0.22f),
                        radius = eyeSize * 0.8f
                    ),
                    topLeft = Offset(ex - eyeSize / 2f + gazeX, ey - eyeSize * eyeLid / 2f),
                    size = Size(eyeSize, eyeSize * eyeLid)
                )
            }

            when (shown) {
                WinExpression.Happy, WinExpression.Amused -> drawArc(
                    color = FaceInk,
                    startAngle = 18f,
                    sweepAngle = 144f,
                    useCenter = false,
                    topLeft = Offset(cx - 5.4f * u, headCy + 4.4f * u),
                    size = Size(10.8f * u, 7f * u),
                    style = Stroke(width = 1.8f * u, cap = StrokeCap.Round)
                )
                WinExpression.Surprised -> drawOval(
                    color = FaceInk,
                    topLeft = Offset(cx - 2.2f * u, headCy + 6.2f * u),
                    size = Size(4.4f * u, 5.2f * u)
                )
                WinExpression.Focused -> drawLine(
                    color = FaceInk,
                    start = Offset(cx - 4.4f * u, headCy + 8.2f * u),
                    end = Offset(cx + 4.4f * u, headCy + 8.2f * u),
                    strokeWidth = 1.8f * u,
                    cap = StrokeCap.Round
                )
                WinExpression.Sleepy -> drawArc(
                    color = FaceInk.copy(alpha = 0.85f),
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - 4.6f * u, headCy + 6.4f * u),
                    size = Size(9.2f * u, 4.4f * u),
                    style = Stroke(width = 1.7f * u, cap = StrokeCap.Round)
                )
                WinExpression.Sad -> drawArc(
                    color = FaceInk,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - 5f * u, headCy + 7.4f * u),
                    size = Size(10f * u, 6f * u),
                    style = Stroke(width = 1.8f * u, cap = StrokeCap.Round)
                )
                WinExpression.Annoyed -> drawLine(
                    color = FaceInk,
                    start = Offset(cx - 4.6f * u, headCy + 8.6f * u),
                    end = Offset(cx + 4.6f * u, headCy + 7.4f * u),
                    strokeWidth = 1.9f * u,
                    cap = StrokeCap.Round
                )
                WinExpression.Neutral -> drawArc(
                    color = FaceInk,
                    startAngle = 22f,
                    sweepAngle = 136f,
                    useCenter = false,
                    topLeft = Offset(cx - 4.8f * u, headCy + 5.6f * u),
                    size = Size(9.6f * u, 6.2f * u),
                    style = Stroke(width = 1.7f * u, cap = StrokeCap.Round)
                )
            }

            rotate(degrees = tiltValue, pivot = Offset(cx, cy + 2f * u)) {
                drawArc(
                    color = GlassRim.copy(alpha = 0.55f),
                    startAngle = 2f,
                    sweepAngle = 176f,
                    useCenter = false,
                    topLeft = Offset(cx - 26f * u, cy + 24f * u),
                    size = Size(52f * u, 17f * u),
                    style = Stroke(width = 1.7f * u, cap = StrokeCap.Round)
                )
            }

            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF232A34), Color(0xFF070A0E)),
                    startY = cy + 33f * u,
                    endY = cy + 40f * u
                ),
                topLeft = Offset(cx - 10f * u, cy + 42f * u),
                size = Size(20f * u, 5.2f * u)
            )
            drawOval(
                color = GlassRim.copy(alpha = 0.28f),
                topLeft = Offset(cx - 10f * u, cy + 40f * u),
                size = Size(20f * u, 5.4f * u),
                style = Stroke(width = 0.8f * u)
            )
        }
    }
}

@Composable
fun WinSphere(
    diameter: Dp = 160.dp,
    expression: WinExpression = WinExpression.Neutral,
    animate: Boolean = true,
    modifier: Modifier = Modifier
) {
    WinCharacter(
        height = diameter * 1.18f,
        expression = expression,
        animate = animate,
        modifier = modifier
    )
}
