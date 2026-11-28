package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AetherInk
import com.example.ui.theme.AetherType

object AetherCorners {
    val Pill: Shape = CircleShape
    val Small: Shape = RoundedCornerShape(10.dp)
    val Medium: Shape = RoundedCornerShape(16.dp)
    val Large: Shape = RoundedCornerShape(22.dp)
    val Sheet: Shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
}

/**
 * AETHER Hairline Glass Card on pure AMOLED black (#0A0A0A / #0D0D0D).
 * Lit top-edge rim highlight fading to a whisper hairline at the bottom.
 */
@Composable
fun AetherCard(
    modifier: Modifier = Modifier,
    shape: Shape = AetherCorners.Large,
    containerColor: Color = AetherInk.Charcoal,
    litRim: Boolean = false,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val rimBrush = if (litRim) {
        Brush.horizontalGradient(
            colors = listOf(
                AetherInk.White.copy(alpha = 0.45f),
                AetherInk.BraveFlame.copy(alpha = 0.65f),
                AetherInk.Edge
            )
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                AetherInk.Edge,
                AetherInk.Hairline,
                AetherInk.Hairline
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
            .border(1.dp, rimBrush, shape)
            .padding(padding),
        content = content
    )
}

@Composable
fun AetherInsetBox(
    modifier: Modifier = Modifier,
    padding: Dp = 12.dp,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(AetherCorners.Medium)
            .background(AetherInk.Deep)
            .border(1.dp, AetherInk.Hairline, AetherCorners.Medium)
            .padding(padding),
        content = content
    )
}

@Composable
fun AetherPillToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    activeTrackColor: Color = AetherInk.White
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val thumbOffset by animateFloatAsState(
        targetValue = if (checked) 22f else 2f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "toggle_thumb"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(width = 46.dp, height = 26.dp)
            .clip(AetherCorners.Pill)
            .background(if (checked) activeTrackColor else AetherInk.Charcoal)
            .border(1.dp, if (checked) activeTrackColor else AetherInk.Edge, AetherCorners.Pill)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) }
            )
            .semantics {
                contentDescription = label
                stateDescription = if (checked) "On" else "Off"
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .padding(start = thumbOffset.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(if (checked) AetherInk.Black else AetherInk.Grey)
        )
    }
}

@Composable
fun AetherPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    lit: Boolean = false,
    enabled: Boolean = true,
    accentColor: Color = AetherInk.White,
    height: Dp = 44.dp
) {
    LiquidGlassButton(
        onClick = { if (enabled) onClick() },
        lit = lit,
        modifier = modifier.height(height)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = text,
                style = AetherType.LabelLarge.copy(
                    color = if (lit) AetherInk.Black else accentColor
                ),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun AetherStatBar(
    stats: List<Triple<String, String, Color>>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(AetherCorners.Medium)
            .background(AetherInk.Deep)
            .border(1.dp, AetherInk.Hairline, AetherCorners.Medium)
    ) {
        stats.forEachIndexed { index, (label, value, color) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = modifier
                    .weight(1f)
                    .padding(vertical = 12.dp, horizontal = 4.dp)
            ) {
                Text(text = label, style = AetherType.Label.copy(color = AetherInk.Grey, fontSize = 10.sp))
                val topSpace = if (label.isNotBlank()) 4.dp else 0.dp
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(topSpace))
                Text(text = value, style = AetherType.MonoValue.copy(color = color, fontSize = 14.sp))
            }
            if (index < stats.size - 1) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp)
                        .background(AetherInk.Hairline)
                )
            }
        }
    }
}

@Composable
fun AetherFileBadge(
    extension: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(36.dp)
            .clip(AetherCorners.Small)
            .background(accent.copy(alpha = 0.15f))
            .border(1.dp, accent.copy(alpha = 0.5f), AetherCorners.Small)
    ) {
        Text(
            text = extension.take(4).uppercase(),
            style = AetherType.MonoMeta.copy(
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        )
    }
}

@Composable
fun AetherNetworkDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 8.dp,
    hasHalo: Boolean = true
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size * 2)
    ) {
        if (hasHalo) {
            Box(
                modifier = Modifier
                    .size(size * 2)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.25f))
            )
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
fun AetherSheetGrabber(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(vertical = 12.dp)
            .width(38.dp)
            .height(4.dp)
            .clip(AetherCorners.Pill)
            .background(AetherInk.Grey.copy(alpha = 0.4f))
    )
}
