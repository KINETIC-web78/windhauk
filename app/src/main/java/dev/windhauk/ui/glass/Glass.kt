package dev.windhauk.ui.glass

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape

private const val GLASS_AGSL = """
uniform float2 uSize;

float sdRoundBox(float2 p, float2 b) {
    float2 q = abs(p) - b + 18.0;
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - 18.0;
}

half4 main(float2 fragCoord) {
    float2 size = max(uSize, float2(1.0));
    float2 p = fragCoord - size * 0.5;
    float2 halfSize = size * 0.5;

    float d = sdRoundBox(p, halfSize);
    float inside = -d;

    float2 dir = p / max(halfSize, float2(1.0));
    float len = clamp(length(dir), 0.0, 1.0);

    // refraction : l'environnement se courbe vers le bord, comme une lentille epaisse
    float2 bent = dir * (1.0 + 0.14 * pow(len, 3.0));

    float glow = 0.5 - 0.4 * clamp(bent.y, -1.0, 1.0);
    half3 env = half3(0.05, 0.06, 0.08) + half3(0.12, 0.15, 0.20) * half(glow);

    float band = 22.0;
    float rim = pow(1.0 - clamp(inside / band, 0.0, 1.0), 2.0);
    float spec = smoothstep(0.9, 0.0, distance(dir, float2(-0.5, -0.7))) * 0.35;

    half3 color = env + half3(rim * 0.55 + spec);
    half alpha = half(clamp(0.38 + rim * 0.38, 0.0, 0.9));
    return half4(color, alpha);
}
"""

/**
 * Surface vitree : refraction par shader AGSL sur Android 13 et plus,
 * repli sur une teinte unie sur les versions anterieures.
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier.clip(shape)) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val shader = remember { RuntimeShader(GLASS_AGSL) }
            Canvas(Modifier.matchParentSize()) {
                shader.setFloatUniform("uSize", size.width, size.height)
                drawRect(brush = ShaderBrush(shader))
            }
        } else {
            Canvas(Modifier.matchParentSize()) {
                drawRect(color = Color.White.copy(alpha = 0.07f))
            }
        }
        content()
    }
}
