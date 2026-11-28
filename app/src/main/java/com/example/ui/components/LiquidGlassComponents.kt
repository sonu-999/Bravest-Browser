package com.example.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AetherInk

/**
 * Premium Liquid Glass Shader & Components (inspired by shader-effects-inc/shaders).
 * Delivers organic light bending, prismatic caustics, and fluid 120hz animations.
 */
@RequiresApi(Build.VERSION_CODES.TIRAMISU)
val LiquidGlassRuntimeShader = RuntimeShader("""
    uniform float2 iResolution;
    uniform float iTime;

    vec4 main(float2 fragCoord) {
        float2 uv = fragCoord / iResolution.xy;
        float2 p = (fragCoord * 2.0 - iResolution.xy) / min(iResolution.x, iResolution.y);
        
        // Fluid refractive bending waves (120hz smooth animation)
        float t = iTime * 0.9;
        float wave1 = sin(p.x * 4.0 + t) * cos(p.y * 4.0 - t);
        float wave2 = sin(length(p) * 6.0 - t * 1.3);
        float disp = (wave1 + wave2) * 0.05;
        
        // Prismatic light dispersion & caustics
        float r = sin(p.x * 3.2 + t + disp) * 0.5 + 0.5;
        float g = cos(p.y * 3.2 - t - disp) * 0.5 + 0.5;
        float b = sin((p.x + p.y) * 2.5 + t) * 0.5 + 0.5;
        
        vec3 glassBase = vec3(0.02, 0.03, 0.07);
        vec3 caustics = vec3(r, g, b) * 0.28;
        vec3 color = glassBase + caustics;
        
        return vec4(color, 0.95);
    }
""")

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "liquid_glass_bg_120hz")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "bg_time_anim"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val hasAgsl = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                val brush = if (hasAgsl) {
                    try {
                        LiquidGlassRuntimeShader.setFloatUniform("iResolution", size.width, size.height)
                        LiquidGlassRuntimeShader.setFloatUniform("iTime", time)
                        ShaderBrush(LiquidGlassRuntimeShader)
                    } catch (_: Throwable) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0D101A),
                                Color(0xFF030408)
                            )
                        )
                    }
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0D101A),
                            Color(0xFF030408)
                        )
                    )
                }
                onDrawBehind {
                    drawRect(brush)
                }
            },
        content = content
    )
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Shape = AetherCorners.Medium,
    borderWidth: Dp = 1.dp,
    borderColor: Color = AetherInk.Edge,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "liquid_glass_120hz")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time_anim"
    )

    Box(
        modifier = modifier
            .clip(cornerRadius)
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = listOf(
                        AetherInk.White.copy(alpha = 0.4f),
                        AetherInk.Edge,
                        AetherInk.BraveFlame.copy(alpha = 0.35f),
                        AetherInk.Hairline
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(600f, 600f)
                ),
                shape = cornerRadius
            )
            .drawWithCache {
                val hasAgsl = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                val brush = if (hasAgsl) {
                    try {
                        LiquidGlassRuntimeShader.setFloatUniform("iResolution", size.width, size.height)
                        LiquidGlassRuntimeShader.setFloatUniform("iTime", time)
                        ShaderBrush(LiquidGlassRuntimeShader)
                    } catch (_: Throwable) {
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF161B28),
                                Color(0xFF090B12)
                            )
                        )
                    }
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF161B28),
                            Color(0xFF090B12)
                        )
                    )
                }
                onDrawBehind {
                    drawRect(brush)
                    // Specular top-rim highlight for glass refraction depth
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.4f
                        )
                    )
                }
            }
            .padding(16.dp),
        content = content
    )
}

@Composable
fun LiquidGlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Shape = AetherCorners.Pill,
    lit: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "liquid_glass_btn_120hz")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "btn_time_anim"
    )

    Box(
        modifier = modifier
            .clip(cornerRadius)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (lit) {
                        listOf(
                            AetherInk.BraveFlame,
                            AetherInk.White.copy(alpha = 0.6f),
                            AetherInk.BraveFlame.copy(alpha = 0.4f)
                        )
                    } else {
                        listOf(
                            AetherInk.White.copy(alpha = 0.3f),
                            AetherInk.Edge,
                            AetherInk.Hairline
                        )
                    },
                    start = Offset(0f, 0f),
                    end = Offset(300f, 300f)
                ),
                shape = cornerRadius
            )
            .drawWithCache {
                val hasAgsl = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                val brush = if (hasAgsl) {
                    try {
                        LiquidGlassRuntimeShader.setFloatUniform("iResolution", size.width, size.height)
                        LiquidGlassRuntimeShader.setFloatUniform("iTime", time)
                        ShaderBrush(LiquidGlassRuntimeShader)
                    } catch (_: Throwable) {
                        Brush.verticalGradient(listOf(Color(0xFF1E2436), Color(0xFF0D101A)))
                    }
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF1E2436), Color(0xFF0D101A)))
                }
                onDrawBehind {
                    drawRect(brush)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
                            startY = 0f,
                            endY = size.height * 0.5f
                        )
                    )
                }
            }
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        content = content
    )
}
