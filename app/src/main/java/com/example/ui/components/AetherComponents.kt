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
        Brush.verticalGradient(
            listOf(Color(0x4DFFFFFF), Color(0x1AFFFFFF), Color(0x0DFFFFFF))
        )
    } else {
        Brush.verticalGradient(
            listOf(AetherInk.Edge, AetherInk.Hairline, Color(0x0AFFFFFF))
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(containerColor)
            .border(width = 1.dp, brush = rimBrush, shape = shape)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

/**
 * Recessed AMOLED inset container (#050505) with subtle hairline border.
 */
@Composable
fun AetherInsetBox(
    modifier: Modifier = Modifier,
    padding: Dp = 12.dp,
    shape: Shape = AetherCorners.Medium,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(AetherInk.Deep)
            .border(1.dp, AetherInk.Hairline, shape)
            .padding(padding)
    ) {
        content()
    }
}

/**
 * AETHER signature PillToggle: crisp black & white capsule switch with spring motion.
 */
@Composable
fun AetherPillToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    activeTrackColor: Color = AetherInk.White
) {
    val touch = remember { MutableInteractionSource() }
    val pressed by touch.collectIsPressedAsState()
    val across by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium),
        label = "toggle_across"
    )
    val spread by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = spring(dampingRatio = 1f, stiffness = Spring.StiffnessMediumLow),
        label = "toggle_spread"
    )

    val offTrack = Color(0xFF28282C)
    val trackActive = if (enabled) activeTrackColor else Color(0xFF333338)
    val knobColor = if (checked && activeTrackColor == AetherInk.White) {
        AetherInk.Black
    } else if (checked) {
        AetherInk.Black
    } else {
        AetherInk.White
    }

    Canvas(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(width = 48.dp, height = 28.dp)
            .semantics {
                role = Role.Switch
                contentDescription = label
                stateDescription = if (checked) "On" else "Off"
            }
            .clickable(
                interactionSource = touch,
                indication = null,
                enabled = enabled
            ) { onCheckedChange(!checked) }
    ) {
        val inset = 2.5.dp.toPx()
        val tall = size.height - inset * 2f
        val wide = tall + 5.dp.toPx() * spread
        val tone = across.coerceIn(0f, 1f)
        drawRoundRect(
            color = lerp(offTrack, trackActive, tone),
            cornerRadius = CornerRadius(size.height / 2f)
        )
        drawRoundRect(
            color = lerp(AetherInk.OffWhite, knobColor, tone),
            topLeft = Offset(inset + (size.width - inset * 2f - wide) * across, inset),
            size = Size(wide, tall),
            cornerRadius = CornerRadius(tall / 2f)
        )
    }
}

/**
 * Capsule glass pill button in AETHER style.
 */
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
    val bg = when {
        !enabled -> AetherInk.Charcoal
        lit -> accentColor
        else -> AetherInk.Coal
    }
    val fg = when {
        !enabled -> AetherInk.Dim
        lit -> AetherInk.Black
        else -> AetherInk.White
    }
    val borderColor = when {
        !enabled -> AetherInk.Hairline
        lit -> accentColor
        else -> AetherInk.Edge
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(height)
            .clip(AetherCorners.Pill)
            .background(bg)
            .border(1.dp, borderColor, AetherCorners.Pill)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = text,
            style = AetherType.LabelLarge.copy(color = fg),
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Hairline-separated sibling stat bar (zero nested cards).
 */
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
            if (index > 0) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(AetherInk.Hairline)
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = label.uppercase(),
                    style = AetherType.Label.copy(fontSize = 9.5.sp, color = AetherInk.Dim),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = AetherType.MonoValue.copy(color = color),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AetherFileBadge(
    extension: String,
    accent: Color = AetherInk.OffWhite,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(AetherCorners.Small)
            .background(AetherInk.Coal)
            .border(1.dp, accent.copy(alpha = 0.45f), AetherCorners.Small)
            .padding(horizontal = 7.dp, vertical = 4.dp)
    ) {
        Text(
            text = extension.ifBlank { "FILE" }.take(6).uppercase(),
            style = AetherType.MonoMeta.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            ),
            maxLines = 1
        )
    }
}

@Composable
fun AetherNetworkDot(
    color: Color,
    size: Dp = 9.dp,
    hasHalo: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(if (hasHalo) size * 1.9f else size)
    ) {
        if (hasHalo) {
            Box(
                modifier = Modifier
                    .size(size * 1.8f)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.22f))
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
fun AetherSheetGrabber(modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 38.dp, height = 4.dp)
                .clip(AetherCorners.Pill)
                .background(AetherInk.White.copy(alpha = 0.30f))
        )
    }
}
